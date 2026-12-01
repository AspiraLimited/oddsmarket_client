#!/usr/bin/env bash
# See document INTERNAL-PUBLISH-JAR.md for publishing instructions
set -euo pipefail

./mvnw clean install deploy -pl client,api

# Step 4 of the publishing process is manual: the GitHub release is created after the artifact is published.
version=$(awk -F'[<>]' '/^    <version>/ {print $3; exit}' client/pom.xml)
echo
echo "=================================================================="
echo " Client $version is published."
echo " Next step: create the GitHub release with tag $version"
echo " (step 4 in INTERNAL-PUBLISH-JAR.md)."
echo "=================================================================="
