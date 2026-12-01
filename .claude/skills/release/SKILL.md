---
name: release
description: Prepare and create the GitHub release for the published oddsmarket client version (step 4 of INTERNAL-PUBLISH-JAR.md). Drafts the title and release notes, proposes the tag, and creates the release only after explicit confirmation.
disable-model-invocation: true
---

# Release the oddsmarket client on GitHub

Use after `./deploy.sh` has published the `client` artifact. The publishing process and the version rules are
described in `INTERNAL-PUBLISH-JAR.md`; do not duplicate or change them here. This skill never bumps versions,
never runs `deploy.sh` and never pushes branches.

Creating a release is an outward-facing action. Gather information first (read-only), show the draft, and run
`gh release create` only after the user explicitly confirms.

## 1. Gather facts (read-only)

1. `git fetch origin --tags`, then take the client version from the project-level `<version>` of `client/pom.xml`
   on the target commit (default target: the tip of `origin/master`, unless the user names another commit).
   The version at the target commit must be the one that was published; if it differs from the local pom, stop and ask.
2. Check that the release does not exist yet: `gh release view <version>` and `git tag -l <version>`.
   If either exists, stop and tell the user.
3. Find the previous tag (`git tag --sort=-v:refname | head`) and the previous GitHub release (`gh release list`).
   They may differ: some versions were published to Maven without a tag or release.
4. List changes since the previous tag: `git log --oneline <previous-tag>..<target>` and `git diff --stat`.
   Only changes visible to library users matter (`api`, `client`, `trading-feed-client`, `ws-events-client`);
   demo apps are mentioned only if the change is notable.
5. If the client version was bumped more than once since the previous tag, the release also covers the untagged
   versions in between: put them into a separate "Also included since <previous-tag>" section.
6. Read the style of recent releases: `gh release view <tag> --json name,body` for the last two or three.

## 2. Draft

- **Tag**: exactly the client version, no `v` prefix (for example `4.8.6`), pointing at the target commit.
- **Title**: `<version> - <short summary>` (for example `4.7.6 - added sport periods endpoint`).
- **Notes**, in English:
  - `## What's Changed` with short bullets describing user-visible behaviour; put class and endpoint names in backticks.
  - State explicitly when there are no public API changes or no action is needed when upgrading.
  - Optional `## Also included since <previous-tag>` section (see step 1.5).
  - Link to the wiki page when the change adds or changes an endpoint and a wiki page exists.
- Do not invent details: every bullet must be backed by the diff or a commit message.

## 3. Confirm

Show the user the tag, the target commit (short SHA and subject), the title and the notes. Ask for confirmation or
edits. Do not create anything before an explicit "yes".

## 4. Create

After confirmation, write the notes to a temporary file outside the repository and run:

```
gh release create <version> --target <full-commit-sha> --title "<title>" --notes-file <notes-file>
```

Do not use `--generate-notes`, and do not create or push the tag separately: `gh release create` creates it.
Print the release URL at the end. If the command is denied or fails, report it and ask how to proceed
instead of retrying in another way.
