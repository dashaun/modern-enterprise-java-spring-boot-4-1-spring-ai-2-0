<!-- .slide: data-background-color="#6db33f" -->
# Modern Enterprise Java
## Platform discipline + bounded intelligence

Notes:
Resolve the opening: move data safely and decisions safely. (0:45)

---

## Copy These Patterns First

1. Keep transports thin; share one domain workflow.
2. Treat tools as narrow, tested capabilities.
3. Bound correction with validation, feedback, and fallback.
4. Propagate and export context before debugging prompts.
5. Make the local system reproducible.

Notes:
These are the take-home strategies promised in the abstract. (1:30)

---

## The Repository Is the Handout

```bash
./mvnw test
./scripts/preflight.sh
```

README → startup, demo scenarios, and recovery

[DaShaun.com](https://dashaun.com)

Notes:
Invite questions. Leave the commands visible. (remaining time)
