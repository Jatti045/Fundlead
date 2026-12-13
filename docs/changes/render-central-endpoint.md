# Use the alternate Maven Central endpoint for container builds

Issue or originating request: Render deployment failed again after #81.
Type: infrastructure

## Requirements

Restore Render's ability to resolve the Spring Boot 4.0.3 parent. The deployment log after #81 shows that forcing fresh lookups on the original endpoint still returned artifact-not-found on all three attempts.

## Acceptance criteria

- AC-1 Route Maven Central lookups for the Docker build through the official alternate HTTPS endpoint.
- AC-2 Preserve dependency versions and pass the backend release image rehearsal.

## Design and implementation

Implementation and level 3 architecture review apply to the release build. Scope the Maven mirror to Central in a settings file passed only to the Docker build. Use the same settings for model validation and packaging so both phases resolve artifacts consistently. The runtime stage continues to receive only the packaged JAR.

## Verification

Both Maven Central endpoints returned HTTP 200 with identical SHA-256 hashes for the Spring Boot 4.0.3 parent POM. The GitHub release image rehearsal will exercise the alternate endpoint from a clean container.

## Risks, rollout and rollback

Render's response from the alternate endpoint must be confirmed by a deployment. Reverting restores the original endpoint. Application and database configuration are unchanged.

## Independent review and disposition

Pending independent review on the PR head.
