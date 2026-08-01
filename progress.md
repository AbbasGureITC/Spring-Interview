```json
{
  "tier": "core",
  "sentInTier": ["C1", "C2", "C3", "C4", "C5", "C6", "C7", "C8"],
  "history": [
    {"date": "2026-07-26", "id": "C1", "topic": "service hard to unit test without booting Spring"},
    {"date": "2026-07-29", "id": "C2", "topic": "two beans, same interface, app won't start"},
    {"date": "2026-07-31", "id": "C3", "topic": "config value always reads as default despite yml being set"},
    {"date": "2026-07-31", "id": "C4", "topic": "service depending on an interface fails to start after a refactor"},
    {"date": "2026-08-01", "id": "C5", "topic": "grouped config properties never bind, always default after a yml reorg"},
    {"date": "2026-08-01", "id": "C6", "topic": "two services depend on each other, app won't start"},
    {"date": "2026-08-01", "id": "C7", "topic": "feature stopped applying after shipping, component never found at runtime"},
    {"date": "2026-08-01", "id": "C8", "topic": "startup setup logic silently uses a value that isn't populated yet"}
  ]
}
```
