#!/usr/bin/env python
from pathlib import Path
import os
import json
import shutil
import subprocess
import xml.etree.ElementTree as ET
from functools import lru_cache

maven_install_lock = Path("maven_install.lock")
assert maven_install_lock.is_file()
COURSIER = os.environ.get("COURSIER") or shutil.which("cs") or shutil.which("coursier")
assert COURSIER, "Could not find coursier"

with maven_install_lock.open('r') as fp:
    maven_lock = json.load(fp)

# POM license names are free-form; map common spellings to SPDX identifiers.
SPDX_BY_NAME = {
    "apache 2.0": "Apache-2.0",
    "apache license 2.0": "Apache-2.0",
    "apache license, version 2.0": "Apache-2.0",
    "apache-2.0": "Apache-2.0",
    "bsd 3-clause license": "BSD-3-Clause",
    "bsd-3-clause": "BSD-3-Clause",
    "eclipse public license - v 2.0": "EPL-2.0",
    "eclipse public license v2.0": "EPL-2.0",
    "eclipse public license version 2.0": "EPL-2.0",
    "gplv2 with classpath exception": "GPL-2.0-with-classpath-exception",
    "gplv2+ce": "GPL-2.0-with-classpath-exception",
    "mit": "MIT",
    "mit license": "MIT",
    "mit-0": "MIT-0",
    "mozilla public license version 2.0": "MPL-2.0",
    "the 3-clause bsd license": "BSD-3-Clause",
    "the apache license, version 2.0": "Apache-2.0",
    "the apache software license, version 2.0": "Apache-2.0",
    "the mit license": "MIT",
}

def fetch_pom(repo_url, group, name, version):
    print(f"Fetching pom {group}:{name}:{version}")
    coordinate = f"{group}:{name}:{version}"
    for artifact_type in [["-A","pom"], []]:
        out = subprocess.run([COURSIER, "fetch", *artifact_type, "-r", repo_url, coordinate], stdout=subprocess.PIPE, stderr=subprocess.DEVNULL, text=True, check=True).stdout.strip()
        if not out: continue
        path = Path(out.splitlines()[0])
        return path.parent / f"{name}-{version}.pom"

@lru_cache
def get_pom(repo_url, package, version_hint = None):
    group, name, *extra = package.split(":")
    if extra:
        print("Ignoring package extra", extra)
    artifact = maven_lock['artifacts'].get(f'{group}:{name}', {})
    version = version_hint or artifact.get('version')
    if version is None:
        return {}
    pom_file = fetch_pom(repo_url, group, name, version)
    print("Loading pom from", pom_file)
    with pom_file.open('r') as fp:
        project = ET.parse(fp).getroot()
    metadata = {}
    parent = pomelem(project, 'parent')
    if parent is not None:
        parent_package = f"{pomtext(pomelem(parent, 'groupId'))}:{pomtext(pomelem(parent, 'artifactId'))}"
        metadata.update(get_pom(repo_url, parent_package, pomtext(pomelem(parent, 'version'))))
    license = pomelem(pomelem(project, 'licenses'), 'license')
    if license is not None:
        license_name = ' '.join((pomtext(pomelem(license, 'name')) or '').lower().split())
        metadata['license'] = SPDX_BY_NAME.get(license_name) or metadata.get('license')
    organization = pomelem(project, 'organization')
    if organization is not None:
        metadata['supplier'] = pomtext(pomelem(organization, 'name')) or metadata.get('supplier')
        metadata['supplier_url'] = pomtext(pomelem(organization, 'url')) or metadata.get('supplier_url')
    if not metadata.get('supplier'):
        developer = pomelem(pomelem(project, 'developers'), 'developer')
        supplier = pomtext(pomelem(developer, 'organization'))
        if supplier:
            metadata['supplier'] = supplier
            metadata['supplier_url'] = pomtext(pomelem(developer, 'organizationUrl'))
    return {key: value for key, value in metadata.items() if value}

def pomelem(node, name):
    if node is None: return None
    return node.find('{http://maven.apache.org/POM/4.0.0}' + name)

def pomtext(node):
    if node is None: return None
    return node.text

def scan_repo(repo_url, packages, metadata):
    print(f"Scanning {repo_url}")
    for package in packages:
        print(f"Considering {package}")
        metadata[':'.join(package.split(':')[:2])] = get_pom(repo_url, package)

def scan_lockfile(maven_lock, metadata):
    for repo_url, packages in maven_lock['repositories'].items():
        scan_repo(repo_url, packages, metadata)

def main():
    metadata = {}
    scan_lockfile(maven_lock, metadata)
    overrides_file = Path("maven_metadata_overrides.json")
    overrides = json.load(overrides_file.open()) if overrides_file.is_file() else {}
    for key, values in overrides.items():
        if not key.startswith("_"):
            metadata.setdefault(":".join(key.split(":")[:2]), {}).update(values)
    with Path("maven_metadata.lock").open('w') as fp:
        json.dump({key: {k: v for k, v in value.items() if v is not None} for key, value in sorted(metadata.items()) if value}, fp, indent=2)

if __name__ == "__main__":
    main()
