{
  pkgs ? import <nixpkgs> { },
}:
pkgs.mkShell {
  packages = [
    pkgs.bazelisk
    pkgs.python3
    pkgs.coursier
  ];
}
