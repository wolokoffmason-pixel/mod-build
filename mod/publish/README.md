# How to publish MultiBind on Modrinth — Your Checklist

Everything here is written for someone who's never used Modrinth before. Just work through the numbered steps.

## Step 0 — What you actually need

- The compiled `.jar` from `../build/libs/multibind-1.0.0.jar` (run `gradlew build` first).
- A Modrinth account: **https://modrinth.com/auth/sign-up** (email is enough, GitHub also works).
- ~15 minutes.

## Step 1 — Create the project

1. Log into Modrinth.
2. Top-right avatar → **"Create a project"** → pick **"Mod"**.
3. Fill in:
   - **Name**: `MultiBind`
   - **Slug**: `multibind` (URL slug — must be unique; if taken, try `multi-bind` or `multibind-fabric`)
   - **Summary**: copy from `summary.txt` in this folder.
   - **Description**: click the description box, paste everything from `description.md`.
   - **License**: pick **MIT** (or whatever you want).

## Step 2 — Categories, tags, environment

On the same "create project" page:

- **Categories**: check **Utility** and **Game Mechanics**.
- **Client / Server side**:
  - Client side: **Required**
  - Server side: **Unsupported** (this is a pure client mod)
- **Loaders**: check **Fabric**.
- **Additional info** → set the source link if you push the code to GitHub (optional).

## Step 3 — Icon and banner

- **Icon**: 128×128 PNG. See `icon-spec.md` for what to use. I've drafted a text description you can hand to Figma / Photoshop / an AI image generator.
- **Gallery images** (optional but helps): take 2–3 in-game screenshots on Windows once you build it — the vanilla Controls screen with the "Extra Binds..." button visible, and one of the editor screen with a couple of extras set. Modrinth lets you upload these under Gallery.

## Step 4 — Upload the first version

After the project is created, in the sidebar click **"Versions"** → **"Create a version"**.

- **Version number**: `1.0.0`
- **Version name**: `MultiBind 1.0.0 for 26.3 Snapshot 1`
- **Release channel**: **Beta** (recommended while Minecraft is on snapshots — makes users read the warning; switch to Release once the snapshot line stabilizes).
- **Changelog**: paste `changelog-1.0.0.md`.
- **Supported game versions**: check `26.3-snapshot-1`. Later, tick further snapshots as you re-test.
- **Loaders**: **Fabric**.
- **Dependencies**: click **Add dependency** → search **Fabric API** → mark it as **Required**.
- **Upload the file**: drag in `multibind-1.0.0.jar`.
- Click **Publish version**.

## Step 5 — Submit for review

New projects on Modrinth need moderator approval before they're publicly listed (usually 1–3 days).

- Sidebar → **"Submit for review"**.
- If mods rejected: fix what they say, resubmit — no penalty.

## Step 6 — After it's live

- Share the link (e.g. in `r/fabricmc`, `r/feedthebeast`, the Minecraft snapshot Reddit thread).
- Watch the "Reports" and "Comments" sections. Reply politely, even to negative ones.
- When a new 26.3 snapshot drops:
  1. Update `gradle.properties`.
  2. `gradlew build`.
  3. Upload a new version on Modrinth targeting the new game version.

## What I've prepared for you in this folder

| File | What you do with it |
|------|---------------------|
| `summary.txt` | Copy into the **Summary** field on Step 1. |
| `description.md` | Copy into the **Description** editor on Step 1. |
| `changelog-1.0.0.md` | Copy into the **Changelog** field on Step 4. |
| `tags-and-metadata.md` | Reference — the exact tags/categories/settings to pick. |
| `icon-spec.md` | Description of the mod icon; use it as a prompt for an image tool. |
| `gallery-shot-list.md` | Screenshot plan — which shots to take once the mod runs. |
| `reddit-post.md` | Optional launch post you can adapt for r/fabricmc. |

## FAQ

**Q: Can I put it on CurseForge too?**
Yes — the same files work. CurseForge needs a Twitch account and the review is slower (~a week). Do Modrinth first.

**Q: I don't have a GitHub / source repo. Is that OK?**
Yes — leave the source-link fields blank. You can add it later.

**Q: Do I need to sign the jar?**
No. Just upload the `.jar` as-is.

**Q: What if Modrinth rejects the project?**
The most common rejections are: missing/tiny description, no clear license, or the mod description implying it does something it can't. Everything I gave you above already meets their content rules.
