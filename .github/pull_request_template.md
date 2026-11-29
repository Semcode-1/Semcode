## Summary of Changes
Briefly describe what was added, updated, or fixed in this Pull Request.

## Related Issues
<!-- Use "Closes #<issue-number>" so GitHub automatically closes the issue on merge -->
- Closes #

## Type of Change
- [ ] Bug fix (`fix/...` branch resolving an open defect)
- [ ] New feature (`feature/...` branch implementing new functionality)
- [ ] Documentation / CI workflow update
- [ ] Release preparation (`release/...` into `master`)

## Verification & Testing Checklist
- [ ] Code compiles cleanly with Java 17 (`mvn clean compile`).
- [ ] Unit tests (`*Test.java`) added/updated and passing.
- [ ] Integration tests (`*IT.java`) added/updated and passing against MySQL World DB.
- [ ] Docker Compose build and container run verified locally (`docker compose up --build`).
- [ ] **Java and Docker CI** GitHub Actions workflow is green (`✓`).
- [ ] Target branch is **`develop`** (or **`master`** for an approved `release/*` branch).
