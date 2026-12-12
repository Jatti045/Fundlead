# Retry Maven project model resolution in the backend image build

Issue or originating request: Maintainer-reported Render deployment failure at 8952fdc.
Type: infrastructure

## Requirements

Investigate the Render image build failure and restore reliable backend image builds.

## Acceptance criteria

- AC-1 Explain the failed build step and verify that the declared Spring Boot parent is published.
- AC-2 Retry a temporary Maven project model lookup failure with bounded attempts. Fail the build if the lookup stays unavailable.
- AC-3 Build the same application artifact and pass the existing backend release image rehearsal.

## Design and implementation

Implementation and level 3 architecture review apply to the release build. Render failed at `mvn clean package -DskipTests` when its Maven Central lookup reported Spring Boot parent 4.0.3 absent. The exact artifact URL returned HTTP 200 during investigation. The log does not establish why the Render lookup returned an artifact-not-found result.

Resolve the Maven project model in a Docker layer keyed on the POM before copying application source. Use Maven's update flag so a cached missing release is checked again on each attempt. Limit retries to model validation. Compilation and packaging still run once with the existing dependency versions and runtime image.

## Verification

Maven Central returned HTTP 200 for the exact parent POM from the deployment log. The Dockerfile retry command passed shell fault injection for immediate success, recovery after one or two failures, and failure after all three attempts. Hadolint and diff checks passed. Both local Docker builds encountered a network-unreachable error from the container to Maven Central. Full image verification will run in GitHub Actions.

## Risks, rollout and rollback

Persistent Maven Central failures still stop the build. Reverting the Dockerfile restores the previous build behavior.

## Independent review and disposition

Pending independent review on the PR head.
