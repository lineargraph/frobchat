load("@package_metadata//providers:package_attribute_info.bzl", "PackageAttributeInfo")

# The kind of the PackageAttributeInfo provided by supplier targets.
KIND = "build.bazel.attribute.supplier"

def _supplier_impl(ctx):
    attribute = {
        "name": ctx.attr.entity_name,
        "type": ctx.attr.type,
    }
    if ctx.attr.url:
        attribute["url"] = ctx.attr.url
    if ctx.attr.email:
        attribute["email"] = ctx.attr.email

    output = ctx.actions.declare_file("{}.package-attribute.json".format(ctx.attr.name))
    ctx.actions.write(
        output = output,
        content = json.encode(attribute),
    )

    return [
        DefaultInfo(files = depset(direct = [output])),
        PackageAttributeInfo(
            kind = KIND,
            attributes = output,
        ),
    ]

_supplier = rule(
    implementation = _supplier_impl,
    attrs = {
        "entity_name": attr.string(
            mandatory = True,
            doc = "The name of the organization or person that supplies the package.",
        ),
        "type": attr.string(
            default = "organization",
            values = ["organization", "person"],
            doc = "Whether the supplier is an organization or a person.",
        ),
        "url": attr.string(
            doc = "The URL of the supplying entity.",
        ),
        "email": attr.string(
            doc = "The email address of the supplying entity.",
        ),
    },
)

def supplier(
        *,
        name,
        entity_name,
        type = "organization",
        url = "",
        email = "",
        tags = None,
        visibility = None):
    """Declares the supplier of a package.

    Pass the target to `attributes` of a `package_metadata` target:

    ```starlark
    load("@package_metadata//rules:package_metadata.bzl", "package_metadata")
    load("//bazel:supplier.bzl", "supplier")

    package_metadata(
        name = "package_metadata",
        attributes = [":supplier"],
        purl = "pkg:generic/example@1.0.0",
    )

    supplier(
        name = "supplier",
        entity_name = "Example Corp",
        url = "https://example.com",
    )
    ```

    Args:
      name: A unique name for this target.
      entity_name: The name of the supplying organization or person.
      type: `organization` or `person`; defaults to `organization`.
      url: The URL of the supplying entity.
      email: The email address of the supplying entity.
      tags: A list of arbitrary tags to apply to this target.
      visibility: The visibility of this target.
    """
    _supplier(
        name = name,
        entity_name = entity_name,
        type = type,
        url = url,
        email = email,
        tags = tags,
        visibility = visibility,
        applicable_licenses = [],
    )
