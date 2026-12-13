# Changelog

All changes made to this project and its setup, with the reason for each.
Newest entries go at the top.

---

## 2026-12-13: Fixed two schema typos

### Updated

| What | Where | Why |
|------|-------|-----|
| `Booking.java` | `src/main/java/.../entity/Booking.java` | Renamed the `booking_guest` join column from `huest_id` to `guest_id` (typo). Database change: the column in `booking_guest` becomes `guest_id`. |
| `BookingStatus.java` | `src/main/java/.../entity/enums/BookingStatus.java` | Renamed the enum value `RESERVERD` to `RESERVED` (typo). The value is stored as text in `booking.booking_status`, so it was fixed before any real bookings exist. Database change: the check constraint now allows `'RESERVED'`. |

**Database note:** `ddl-auto = create-drop` rebuilds the tables on the next start, so no manual migration is needed. If you switch to `update` first, the old `huest_id` column and the old check constraint would remain, so restart once with `create-drop` before switching.

---

## 2026-12-13: Claude must ask before pushing to GitHub

### Updated

| What | Where | Why |
|------|-------|-----|
| Claude Code permission rules (`permissions.ask`) | `C:\Users\chait\.claude\settings.json` (your user settings, not in this repo) | So Claude can never push to GitHub without your approval. Claude Code now shows a permission prompt before running `git push`, `gh pr create`, `gh pr merge`, `gh repo create` or `gh release create`, from either Bash or PowerShell. |

**Why user settings:** the rule then applies whether Claude is opened from the outer or the inner `airBnbApp` folder, and in your other projects too. Because the file isn't in the repo, it never gets pushed.

**Limits:** this only controls Claude. It doesn't stop you from running `git push` yourself, and it doesn't protect `main` on GitHub. Branch protection (see "Still to do" below) is still needed for that.

---

## 2026-12-13: Payment timestamps and User → Guest link

### Updated

| What | Where | Why |
|------|-------|-----|
| `Payment.java` | `src/main/java/.../entity/Payment.java` | Added `createdAt` and `updatedAt`, which Hibernate fills in automatically (`@CreationTimestamp` / `@UpdateTimestamp`), so every payment records when it was made and last changed. This matches the timestamps already in `Booking`. Also removed two duplicate imports and tidied spacing. Adds columns `created_at` and `updated_at` to the `payment` table. |
| `User.java` | `src/main/java/.../entity/User.java` | Added `@OneToMany(mappedBy = "user") Set<Guest> guests`, so you can get a user's saved guests from the user. No database change: `Guest` still owns the `user_id` column. |

### Things to watch

- `User` and `Guest` now point at each other. Don't return them directly as JSON from a controller (use DTOs or `@JsonIgnore`), and don't add Lombok `@Data`, `@ToString` or `@EqualsAndHashCode` to them. Either would cause an infinite loop.

### Known issues (already there, not fixed yet)

- ~~`Booking.java` names the join column `huest_id`; it should be `guest_id`.~~ Fixed (see "Fixed two schema typos").
- `Guest.user` has no `nullable = false`, so a guest can be saved without a user.

---

## 2026-12-13: Branch workflow and automatic build checks

### Created

| What | Where | Why |
|------|-------|-----|
| `CHANGELOG.md` | Project root, committed to `pre-main` | Keeps a readable record of every change and the reason behind it. |
| GitHub Actions workflow `.github/workflows/build.yml` | `main` branch, commit `c364a21` | Builds the app and runs the tests on every push and pull request to `main` or `pre-main`, so broken code (including a badly resolved merge conflict) is caught before it reaches `main`. |
| `pre-main` branch | Local and GitHub, created from `main` | A safety stage: work is merged and checked in `pre-main` first, and only goes to `main` through a pull request once the build passes. |

#### What the workflow does

1. Starts a temporary PostgreSQL 17 database. The Spring Boot test (`contextLoads`) needs a database to start. It uses a throwaway CI password, not your real one.
2. Sets up Java 25 to match `pom.xml`.
3. Makes `mvnw` executable. Git stored it without execute permission because it was committed from Windows.
4. Runs `./mvnw -B verify`, which compiles the code and runs all tests.

### Still to do (manual, on GitHub)

- [ ] Add branch protection to `main`: require a pull request, require the `build` check to pass, and don't allow bypassing.
- [ ] Optionally add the same protection to `pre-main`.

**Why:** Without these rules on GitHub, nothing stops a direct `git push` to `main`. The branch and workflow alone don't enforce anything.

---

## 2026-12-13: Connected the project to GitHub

### Created

| What | Where | Why |
|------|-------|-----|
| First commit `f32bc57` "Initial commit: entities and project setup" | `main` branch | Saved the existing project (21 files: Maven setup, entities, enums, config, test) as the starting point in Git history. |
| Remote `origin` → `https://github.com/ChaitanyaGupt/airBnbApp.git` | Local Git config | Links the local repository to the GitHub repository so code can be pushed. |
| `main` branch on GitHub | GitHub | First push of the project. Local `main` now tracks `origin/main`. |

### Updated

| What | Where | Why |
|------|-------|-----|
| Git `user.name` and `user.email` | Global Git config on this computer | Git needs an author name and email to make any commit. |
| `Inventory.java` | `src/main/java/.../entity/Inventory.java` | Your own edits, which were unstaged at the time. They were staged so the first commit included them. |

### Checked (no change needed)

| What | Result |
|------|--------|
| `application.properties` | The database password comes from the `${DB_PASSWORD}` environment variable, so no secret was pushed to GitHub. |

### Deleted

Nothing has been deleted.

---

## Notes

- The Git repository is in the **inner** folder `C:\Users\chait\Downloads\airBnbApp\airBnbApp`. Run Git commands from there, not from the outer `airBnbApp` folder.
- Before running the app locally, set the database password in your terminal: `$env:DB_PASSWORD = "your-postgres-password"`.
