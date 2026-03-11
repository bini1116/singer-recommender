# Admin Operations And Data Sync Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Build a management-first admin backend with batch operations, online singer data sync, and a recommendation center that exposes data-driven recommendation evidence.

**Architecture:** Extend the existing Spring Boot admin surface instead of creating a new subsystem. Add admin-only APIs for batch actions, external singer sync, recommendation preview/config/log views, then wire them into the existing Vue `Admin.vue` console as new tabs and toolbars.

**Tech Stack:** Spring Boot 2.x, MyBatis-Plus, MySQL, Vue 3, Element Plus, Vite, nginx

---

### Task 1: Add durable admin data models

**Files:**
- Create: `backend/src/main/java/com/singer/entity/RecommendRunLog.java`
- Create: `backend/src/main/java/com/singer/mapper/RecommendRunLogMapper.java`
- Create: `backend/src/main/java/com/singer/dto/AdminBatchUserStatusDTO.java`
- Create: `backend/src/main/java/com/singer/dto/SingerSyncSearchDTO.java`
- Create: `backend/src/main/java/com/singer/dto/SingerSyncImportDTO.java`
- Create: `backend/src/main/java/com/singer/dto/AdminRecommendQueryDTO.java`
- Create: `backend/src/main/java/com/singer/dto/RecommendConfigUpdateDTO.java`
- Create: `backend/src/main/java/com/singer/vo/SingerSyncCandidateVO.java`
- Create: `backend/src/main/java/com/singer/vo/SingerSyncPreviewVO.java`
- Create: `backend/src/main/java/com/singer/vo/AdminRecommendRunLogVO.java`
- Modify: `sql/create_track_tables.sql`

**Step 1: Define the persistence shape**

Add a `recommend_run_log` table with:
- `id`
- `admin_user_id`
- `target_user_id`
- `algorithm_type`
- `limit_count`
- `candidate_count`
- `result_count`
- `status`
- `message`
- `duration_ms`
- `created_time`

**Step 2: Create DTOs and VOs**

Cover:
- batch user status updates
- sync keyword/source/limit input
- sync import payload
- recommendation query filters
- recommendation config editing payload
- sync candidate/preview display models
- recommendation run log output model

**Step 3: Verify compile scope**

Run: `cd backend && mvn -q -DskipTests compile`
Expected: compile succeeds with new classes visible

---

### Task 2: Implement singer online sync service

**Files:**
- Create: `backend/src/main/java/com/singer/service/AdminSingerSyncService.java`
- Create: `backend/src/main/java/com/singer/service/impl/AdminSingerSyncServiceImpl.java`
- Create: `backend/src/main/java/com/singer/util/ExternalMusicApiClient.java`
- Modify: `backend/src/main/java/com/singer/entity/Singer.java` only if extra source fields become necessary
- Modify: `backend/src/main/resources/application.yml`

**Step 1: Add external client wrappers**

Implement read-only HTTP access for:
- `MusicBrainz` artist search/details
- `TheAudioDB` artist/album/track enrichment

**Step 2: Map external data into local preview objects**

Produce a normalized preview shape:
- singer name
- aliases/source id
- avatar/photo
- genre
- country
- description
- albums JSON
- songs JSON

**Step 3: Implement duplicate detection**

Detect by:
- exact singer name
- existing `neteaseId` / source id if present
- alias fallback

**Step 4: Implement import**

Import flow:
- preview
- choose `create` or `update`
- write local singer record
- preserve existing local values when imported value is empty

**Step 5: Verify manually**

Run: `cd backend && mvn -q -DskipTests compile`
Expected: external sync service compiles

---

### Task 3: Add admin APIs for batch operations, sync, and recommendation center

**Files:**
- Modify: `backend/src/main/java/com/singer/controller/AdminController.java`
- Create: `backend/src/main/java/com/singer/service/AdminRecommendService.java`
- Create: `backend/src/main/java/com/singer/service/impl/AdminRecommendServiceImpl.java`
- Modify: `backend/src/main/java/com/singer/config/WebConfig.java`
- Modify: `backend/src/main/java/com/singer/config/RecommendProperties.java`

**Step 1: Add batch user management API**

Add endpoint:
- `PUT /api/admin/users/batch-status`

**Step 2: Add singer sync APIs**

Add endpoints:
- `GET /api/admin/singer-sync/search`
- `POST /api/admin/singer-sync/preview`
- `POST /api/admin/singer-sync/import`

**Step 3: Add recommendation center APIs**

Add endpoints:
- `GET /api/admin/recommendations/preview`
- `GET /api/admin/recommendations/config`
- `PUT /api/admin/recommendations/config`
- `GET /api/admin/recommendations/logs`

`preview` must:
- accept target user + algorithm + limit
- call existing `RecommendService`
- return score breakdown and evidence
- write one run log row

**Step 4: Keep config changes safe**

Allow only bounded edits for:
- `cfScore`
- `contentScore`
- `hybridCf`
- `hybridCb`
- `halfLifeDays`
- `maxPerGenre`

**Step 5: Verify via build**

Run: `cd backend && mvn -q -DskipTests package`
Expected: backend jar builds successfully

---

### Task 4: Extend frontend admin API client

**Files:**
- Modify: `frontend/src/api/admin.js`

**Step 1: Add batch user methods**

Add:
- `updateAdminUsersBatchStatus`

**Step 2: Add singer sync methods**

Add:
- `searchSingerSyncCandidates`
- `previewSingerSyncImport`
- `importSingerSyncCandidate`

**Step 3: Add recommendation center methods**

Add:
- `getAdminRecommendationPreview`
- `getAdminRecommendationConfig`
- `updateAdminRecommendationConfig`
- `getAdminRecommendationLogs`

**Step 4: Verify lint-level correctness**

Run: `cd frontend && npm run build`
Expected: Vite build passes

---

### Task 5: Upgrade admin UI for complete management workflows

**Files:**
- Modify: `frontend/src/views/Admin.vue`

**Step 1: Add batch user operation bar**

UI actions:
- batch disable
- batch restore
- selection count

**Step 2: Add “数据同步中心” tab**

Include:
- keyword search
- candidate list
- preview drawer
- import action
- duplicate hints

**Step 3: Add “推荐中心” tab**

Include:
- user selector / user id input
- algorithm selector
- limit selector
- preview table
- score columns (`recommendScore`, `cfScore`, `contentScore`, `qualityScore`)
- evidence drawer
- config form
- run log table

**Step 4: Add export button placeholders only if they are functional**

Prefer CSV export for:
- recommendation preview rows
- sync preview rows

**Step 5: Verify**

Run: `cd frontend && npm run build`
Expected: build passes without template/runtime compile errors

---

### Task 6: Rebuild and verify the integrated admin console

**Files:**
- Modify only if required by deployment issues: `frontend/nginx.conf`, `docker-compose.yml`

**Step 1: Rebuild frontend**

Run: `docker compose -p singer build frontend`

**Step 2: Recreate frontend container**

Run: `docker compose -p singer up -d --force-recreate frontend`

**Step 3: Rebuild backend if backend APIs changed**

Run: `docker compose -p singer build backend`

**Step 4: Recreate backend container**

Run: `docker compose -p singer up -d --force-recreate backend`

**Step 5: Smoke-check**

Verify:
- admin page loads
- batch user action requests return `200`
- sync search endpoint responds
- recommendation preview endpoint responds with evidence fields
- recommendation logs endpoint returns recent runs

---

### Task 7: Document residual risks

**Files:**
- Modify: `docs/plans/2026-03-07-admin-operations-and-data-sync.md`

**Step 1: Append outcome notes**

Document:
- what shipped
- what was intentionally deferred
- what still depends on third-party API rate limits or credentials

**Step 2: Final verification note**

Record exact commands used for backend/frontend verification.
