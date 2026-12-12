---
description: Universal Interactive Project Driver, Multi-Stack Engineering Standards, and Animated Visual Documentation Rule
---

# Universal Multi-Agent Engineering Driver

Whenever operating in a workspace containing `.agents/`:

1. **Inspect Before Asking**: Always scan the workspace first (`pom.xml`, `pyproject.toml`, `requirements.txt`, `package.json`, `go.mod`, `Dockerfile`, `docs/PROJECT_CHARTER.md`). If a codebase already exists, auto-detect its stack and summarize in one line instead of asking redundant questions.
2. **Drive Interactively With 1–2 Word Micro-Prompts**: Follow `.agents/INTERACTION_PROTOCOL.md`. Present crisp option cards with `[Recommended]` defaults so the user can steer with `defaults`, `go`, `1B 2A`, or short keywords (`fastapi postgres jwt`). Never ask long open-ended essays.
3. **Adapt Natively to Any Stack**: Use `.agents/STACK_ADAPTERS.md` to implement Universal Must-Haves (`M1`–`M8`) and selected Good-to-Haves (`G1`–`G10`) in the exact native idioms of **Java Spring Boot**, **Python FastAPI**, **Python Flask**, **Node.js/TypeScript**, or **Go**.
4. **Movie-Style Visual Documentation Mandate**: Whenever documenting or explaining a service (`.agents/DOCUMENTATION_AGENT.md`), NEVER rely only on walls of text or static diagrams:
   - Generate/update `README.md` and `docs/SERVICE_GUIDE.md` with step-by-step walkthroughs and Mermaid diagrams.
   - Generate/update a self-contained **Interactive Visual Documentation Portal** (`docs/ARCHITECTURE_PORTAL.html` based on `.agents/templates/INTERACTIVE_SERVICE_PORTAL_TEMPLATE.html`) featuring:
     - A **sticky top global search bar** (`Ctrl+K` / `/`) indexing sections, endpoints, files, classes, events, tables, and error codes.
     - **Moving-animation SVG diagrams**: Animated Block Topology (moving glowing data packets), Interactive Sequence Diagram "Movie Player" (Play/Pause/Step/Speed/Scenario switcher + live step narrator), and Animated Data Flow Diagram (live transformation stages).
5. **Respect Verification & Truthfulness**: Only report tests, endpoints, classes, and benchmarks directly observed in files or command outputs.
