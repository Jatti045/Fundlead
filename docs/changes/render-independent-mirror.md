# Resolve container dependencies through independent Maven Central infrastructure

Issue or originating request: Render failed to resolve the Spring Boot parent after #82.
Type: infrastructure

## Requirements

Keep the existing Render service and restore dependency resolution when both Central hostnames report the published parent missing.

## Acceptance criteria

- AC-1 Resolve the parent, dependencies and plugins through an independent HTTPS repository with Central available as a fallback.
- AC-2 Pass the existing release image rehearsal.

## Design and implementation

Level 3 architecture review and implementation. The Docker settings previously redirected every Central request to one hostname. Add Google's Maven Central mirror first in a settings profile for releases and retain Maven's default Central repository. This confines the extra repository to image builds. The database migration gate remains a separate release step.

## Verification

The Google mirror served the same Spring Boot 4.0.3 parent SHA-256 as both Central endpoints. CI will exercise the image build. Render access is required to confirm the deployment.

## Independent review and disposition

Pending PR review.
