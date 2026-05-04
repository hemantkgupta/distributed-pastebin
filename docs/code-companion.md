# Code Companion: Design Pastebin

This repository encodes the core Pastebin system-design decisions as small, testable Java modules.

## Contracts represented in code

- `PasteMetadata` owns lifecycle and visibility. `BlobStore` never authorizes reads.
- `InMemoryMetadataStore.transition` rejects stale versions and terminal-state resurrection.
- `InMemoryBlobStore` returns defensive byte copies and rejects object mutation.
- `PasteCacheClassifier` makes cacheability a function of metadata state, not path shape.
- `RuleBasedAbuseScanner` returns structured verdicts; `ScanVerdictApplier` conditionally updates metadata.
- `FragmentEncryptor` models PrivateBin-style client-side encryption boundaries.
- `SignedUrlSigner` models short-lived object-store byte movement after metadata authorization.

## Production mapping

| Companion class | Production analogue |
|---|---|
| `InMemoryMetadataStore` | Spanner table plus transactional state-transition methods |
| `InMemoryBlobStore` | GCS bucket with immutable object keys and inventory export |
| `PasteCacheClassifier` | API/CDN/Redis cache policy code |
| `ScanVerdictApplier` | Pub/Sub/Kafka scanner consumer writing guarded metadata updates |
| `PastebinService` | API service coordinating create/read/delete |
| `BlobReconciler` | GCS inventory plus metadata diff job |

## Key tests

The tests cover ID shape, blob immutability, terminal-state protection, cache decisions, scanner verdict application, encryption/decryption, signed URL expiry, end-to-end create/read/delete, and reconciliation findings.
