package spring.newstracker;

import jakarta.annotation.Nonnull;
import jakarta.persistence.EntityNotFoundException;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.example.newstracker.jooq.Tables.*;
import static org.jooq.impl.DSL.notExists;
import static org.jooq.impl.DSL.selectOne;

@Repository
public class ProjectRepository {
    private final DSLContext dsl;

    ProjectRepository(@Nonnull DSLContext dsl) {
        this.dsl = dsl;
    }

    public Project save(Project project) {
        return dsl.transactionResult(ctx -> {
            var dslCtx = ctx.dsl();

            Long projectId = dslCtx.insertInto(PROJECTS)
                    .set(PROJECTS.USER_ID, project.userId())
                    .set(PROJECTS.NAME, project.name())
                    .returningResult(PROJECTS.ID)
                    .fetchSingle()
                    .getValue(PROJECTS.ID);

            for (Source src : project.src()) {
                addSources(dslCtx, projectId, src);
            }

            for (Tag tag : project.tags()) {
                addTags(dslCtx, projectId, tag);
            }
            return fetchProjectById(dslCtx, projectId);
        });
    }

    public Project getProjectById(Long id) {
        return dsl.transactionResult(ctx -> fetchProjectById(ctx.dsl(), id));
    }

    public List<Project> getMyProjects(Long userId) {
        return dsl.transactionResult(ctx -> {
            var dslCtx = ctx.dsl();

            List<Long> projectsId = dslCtx
                    .select(PROJECTS.ID)
                    .from(PROJECTS)
                    .where(PROJECTS.USER_ID.eq(userId))
                    .fetch(PROJECTS.ID);

            if (projectsId.isEmpty()) {
                throw new EntityNotFoundException("Projects not found for user: " + userId);
            }

            List<Project> projects = new ArrayList<>();

            for (Long id : projectsId) {
                Project project = fetchProjectById(dslCtx, id);
                projects.add(project);
            }
            return projects;
        });
    }

    public Project updateSources(Long id, List<Source> newSources) {
        return dsl.transactionResult(ctx -> {
            var dslCtx = ctx.dsl();

            if (getProjectById(id) == null) {
                throw new EntityNotFoundException("project not found: id=" + id);
            }

            for (Source src : newSources) {
                addSources(dslCtx, id, src);
            }
            return fetchProjectById(dslCtx, id);
        });
    }

    public Project updateTags(Long id, List<Tag> newTags) {
        return dsl.transactionResult(ctx -> {
            var dslCtx = ctx.dsl();

            for (Tag tag : newTags) {
                addTags(dslCtx, id, tag);
            }
            return fetchProjectById(dslCtx, id);
        });
    }

    private void addSources(DSLContext dslCtx, Long projectId, Source src) {
        Long sourceId = dslCtx.insertInto(SOURCES)
                .set(SOURCES.URL, src.url())
                .set(SOURCES.STATUS, src.status().toString())
                .set(SOURCES.LAST_FETCHED_AT, OffsetDateTime.now())
                .returningResult(SOURCES.ID)
                .fetchSingle()
                .getValue(SOURCES.ID);

        dslCtx.insertInto(PROJECT_SOURCES)
                .set(PROJECT_SOURCES.PROJECT_ID, projectId)
                .set(PROJECT_SOURCES.SOURCE_ID, sourceId)
                .execute();
    }

    private void addTags(DSLContext dslCtx, Long projectId, Tag tag) {
        Long tagId = dslCtx.insertInto(TAGS)
                .set(TAGS.TAG, tag.tag())
                .returning(TAGS.ID)
                .fetchSingle(TAGS.ID);

        dslCtx.insertInto(PROJECT_TAGS)
                .set(PROJECT_TAGS.PROJECT_ID, projectId)
                .set(PROJECT_TAGS.TAG_ID, tagId)
                .set(PROJECT_TAGS.CREATED_AT, OffsetDateTime.now())
                .execute();
    }

    public void deleteProject(Long id) {
        dsl.transaction(ctx -> {
            var dslCtx = ctx.dsl();

            List<Long> sourcesId = dslCtx.select(PROJECT_SOURCES.SOURCE_ID)
                    .from(PROJECT_SOURCES)
                    .where(PROJECT_SOURCES.PROJECT_ID.eq(id))
                    .fetch(PROJECT_SOURCES.SOURCE_ID);

            List<Long> tagsId = dslCtx.select(PROJECT_TAGS.TAG_ID)
                    .from(PROJECT_TAGS)
                    .where(PROJECT_TAGS.PROJECT_ID.eq(id))
                    .fetch(PROJECT_TAGS.TAG_ID);

            dslCtx.delete(PROJECT_SOURCES)
                    .where(PROJECT_SOURCES.PROJECT_ID.eq(id))
                    .execute();

            dslCtx.delete(PROJECT_TAGS)
                    .where(PROJECT_TAGS.PROJECT_ID.eq(id))
                    .execute();

            dslCtx.delete(PROJECTS)
                    .where(PROJECTS.ID.eq(id))
                    .execute();

            if (!sourcesId.isEmpty()) {
                dslCtx.delete(SOURCES)
                        .where(SOURCES.ID.in(sourcesId))
                        .and(notExists(
                                selectOne()
                                        .from(PROJECT_SOURCES)
                                        .where(PROJECT_SOURCES.SOURCE_ID.eq(SOURCES.ID))
                        ))
                        .execute();
            }

            if (!tagsId.isEmpty()) {
                dslCtx.delete(TAGS)
                        .where(TAGS.ID.in(tagsId))
                        .and(notExists(
                                selectOne()
                                        .from(PROJECT_TAGS)
                                        .where(PROJECT_TAGS.TAG_ID.eq(TAGS.ID))
                        ))
                        .execute();
            }
        });
    }

    public void deleteSourceFromProject(Long projectId, Long sourceId) {
        dsl.transaction(ctx -> {
            var dslCtx = ctx.dsl();

            dslCtx.delete(PROJECT_SOURCES)
                    .where(PROJECT_SOURCES.PROJECT_ID.eq(projectId))
                    .and(PROJECT_SOURCES.SOURCE_ID.eq(sourceId))
                    .execute();

            dslCtx.delete(SOURCES)
                    .where(SOURCES.ID.eq(sourceId))
                    .and(notExists(
                            selectOne()
                                    .from(PROJECT_SOURCES)
                                    .where(PROJECT_SOURCES.SOURCE_ID.eq(SOURCES.ID))
                    ))
                    .execute();
        });
    }

    public void deleteTagFromProject(Long projectId, Long tagId) {
        dsl.transaction(ctx -> {
            var dslCtx = ctx.dsl();

            dslCtx.delete(PROJECT_TAGS)
                    .where(PROJECT_TAGS.PROJECT_ID.eq(projectId))
                    .and(PROJECT_TAGS.TAG_ID.eq(tagId))
                    .execute();

            dslCtx.delete(TAGS)
                    .where(TAGS.ID.eq(tagId))
                    .and(notExists(
                            selectOne()
                                    .from(PROJECT_TAGS)
                                    .where(PROJECT_TAGS.TAG_ID.eq(TAGS.ID))
                    ))
                    .execute();
        });
    }

    public void deleteSource(Long id) {
        dsl.transaction(ctx -> {
            var dslCtx = ctx.dsl();

            dslCtx.delete(PROJECT_SOURCES)
                    .where(PROJECT_SOURCES.SOURCE_ID.eq(id))
                    .execute();

            dslCtx.delete(SOURCES)
                    .where(SOURCES.ID.eq(id))
                    .execute();
        });
    }

    public void deleteTag(Long id) {
        dsl.transaction(ctx -> {
            var dslCtx = ctx.dsl();

            dslCtx.delete(PROJECT_TAGS)
                    .where(PROJECT_TAGS.TAG_ID.eq(id))
                    .execute();

            dslCtx.delete(TAGS)
                    .where(TAGS.ID.eq(id))
                    .execute();
        });
    }

    private Project fetchProjectById(DSLContext dslCtx, Long id) {
        Project project = dslCtx
                .selectFrom(PROJECTS)
                .where(PROJECTS.ID.eq(id))
                .fetchOptionalInto(Project.class).orElseThrow(() -> new EntityNotFoundException("Project not found: id=" + id));

        Long userId = project.userId();
        String name = project.name();

        List<Source> sources = dslCtx
                .select(SOURCES.fields())
                .from(SOURCES)
                .join(PROJECT_SOURCES)
                .on(SOURCES.ID.eq(PROJECT_SOURCES.SOURCE_ID))
                .where(PROJECT_SOURCES.PROJECT_ID.eq(id))
                .fetchInto(Source.class);

        List<Tag> tags = dslCtx
                .select(TAGS.fields())
                .from(TAGS)
                .join(PROJECT_TAGS)
                .on(TAGS.ID.eq(PROJECT_TAGS.TAG_ID))
                .where(PROJECT_TAGS.PROJECT_ID.eq(id))
                .fetchInto(Tag.class);

        return new Project(
                id,
                userId,
                name,
                sources,
                tags
        );
    }
}