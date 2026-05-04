# distributed-design-pastebin

Java 17 companion repository for the CSE `design-pastebin` topic.

The code models the production invariants from the wiki and blog:

- metadata is the serving authority;
- paste bodies are immutable blobs;
- public IDs are random opaque capability tokens;
- deleted, expired, and flagged pastes are tombstones;
- public active reads can be cached, while private/pending/tombstoned reads cannot share that path;
- abuse scanning is an explicit state machine;
- zero-knowledge mode keeps plaintext outside the server boundary.

## Modules

| Module | Responsibility |
|---|---|
| `design-pastebin-common` | Core records and enums: IDs, visibility, modes, status, metadata, safety verdicts |
| `design-pastebin-id` | Base62 random public ID generation |
| `design-pastebin-content` | Immutable blob store and orphan/dangling reconciliation primitives |
| `design-pastebin-metadata` | In-memory metadata authority with guarded state transitions |
| `design-pastebin-cache` | Cache classification and XFetch-style refresh decision |
| `design-pastebin-abuse` | Rule-based scanner and verdict applier |
| `design-pastebin-security` | AES-GCM envelope and HMAC signed URL helpers |
| `design-pastebin-node` | Composed Pastebin service and reconciliation facade |

## Run

```bash
./gradlew build --console=plain
```

## What this repo intentionally does not do

This is a companion model, not a production web server. It uses in-memory stores to make the system-design contracts testable without cloud credentials. The module boundaries map directly to the production architecture so the in-memory pieces can be replaced by Spanner, GCS, Cloud CDN, Redis, Pub/Sub, and DLP-style scanners.
