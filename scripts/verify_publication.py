"""Check built Maven artifacts before a Central deployment."""

from pathlib import Path
import json
import sys
import xml.etree.ElementTree as ET
import zipfile


ROOT = Path(__file__).resolve().parents[1]
NS = {"m": "http://maven.apache.org/POM/4.0.0"}
ARTIFACTS = {
    "adsfly",
    "adsfly-core",
    "adsfly-admob",
    "adsfly-tapsell",
    "adsfly-yandex",
    "adsfly-ump",
}


def require(condition, message):
    if not condition:
        raise ValueError(message)


def main():
    properties = {}
    for line in (ROOT / "gradle.properties").read_text().splitlines():
        if "=" in line and not line.lstrip().startswith("#"):
            key, value = line.split("=", 1)
            properties[key.strip()] = value.strip()
    group = properties["GROUP"]
    version = properties["VERSION_NAME"]
    repository = Path(sys.argv[1]) if len(sys.argv) > 1 else Path.home() / ".m2/repository"
    group_path = repository.joinpath(*group.split("."))

    for artifact in sorted(ARTIFACTS):
        prefix = group_path / artifact / version / f"{artifact}-{version}"
        for suffix in (".aar", ".pom", ".module", "-sources.jar", "-javadoc.jar"):
            path = Path(str(prefix) + suffix)
            require(path.is_file(), f"Missing artifact: {path}")
            if suffix.endswith((".aar", ".jar")):
                with zipfile.ZipFile(path) as archive:
                    require(archive.testzip() is None, f"Corrupt artifact: {path}")
        pom = ET.parse(str(prefix) + ".pom").getroot()
        for key, expected in (("groupId", group), ("artifactId", artifact), ("version", version)):
            require(pom.findtext(f"m:{key}", namespaces=NS) == expected, f"Wrong {key} for {artifact}")
        license_name = pom.findtext("m:licenses/m:license/m:name", namespaces=NS)
        license_url = pom.findtext("m:licenses/m:license/m:url", namespaces=NS)
        require(bool(license_name and license_url), f"Missing license metadata for {artifact}")

        internal = set()
        for dependency in pom.findall("m:dependencies/m:dependency", NS):
            dependency_group = dependency.findtext("m:groupId", namespaces=NS)
            dependency_id = dependency.findtext("m:artifactId", namespaces=NS)
            dependency_version = dependency.findtext("m:version", namespaces=NS)
            require(dependency_version != "unspecified", f"Unspecified dependency in {artifact}")
            if dependency_group == group:
                require(dependency_id in ARTIFACTS, f"Unpublished project dependency: {dependency_id}")
                require(dependency_version == version, f"Wrong internal version in {artifact}")
                internal.add(dependency_id)
        expected_internal = ARTIFACTS - {"adsfly"} if artifact == "adsfly" else (
            set() if artifact == "adsfly-core" else {"adsfly-core"}
        )
        require(internal == expected_internal, f"Wrong internal dependency graph for {artifact}: {internal}")

        metadata = json.loads(Path(str(prefix) + ".module").read_text())
        component = metadata["component"]
        require(
            (component["group"], component["module"], component["version"]) == (group, artifact, version),
            f"Wrong Gradle module coordinates for {artifact}",
        )
        for variant in metadata["variants"]:
            for dependency in variant.get("dependencies", []):
                if dependency["group"] == group:
                    require(dependency["module"] in ARTIFACTS, f"Unpublished module in {artifact}")
                    require(dependency["version"].get("requires") == version, f"Wrong module version in {artifact}")
        print(f"Verified {group}:{artifact}:{version}")


if __name__ == "__main__":
    main()
