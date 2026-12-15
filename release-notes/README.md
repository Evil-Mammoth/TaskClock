Patch notes for each Simmer release, one file per release tag.

- `vX.Y.Z.md`: notes for that release. The first line (`## ...`) becomes the
  release's title. Pushing a change here updates the release on GitHub without
  rebuilding the app (see `.github/workflows/release-notes.yml`).
- `upcoming.md`: notes for the next build. Each build the workflow publishes uses
  it as its notes. After a build is published, copy it to that build's
  `vX.Y.Z.md`, then write the next build's changes into `upcoming.md`.
