package spring.newstracker;

import jakarta.annotation.Nonnull;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class NewsTrackerService {
    private final ProjectRepository projectRepository;

    public NewsTrackerService(
            ProjectRepository projectRepository
    ) {
        this.projectRepository = projectRepository;
    }

    public Project createProject(
            @Nonnull Long userId,
            @Nonnull String name,
            @Nonnull List<String> srcReq,
            @Nonnull List<String> tagsReq
    ) {
        List<Source> sources = new ArrayList<>();
        for (String url : srcReq) {
            sources.add(new Source(
                    null,
                    url,
                    SourceStatus.ACTIVE,
                    OffsetDateTime.now()
            ));
        }

        List<Tag> tags = new ArrayList<>();
        for (String tag : tagsReq) {
            tags.add(new Tag(
                    null,
                    tag
            ));
        }

        Project project = new Project(
                null,
                userId,
                name,
                sources,
                tags
        );
        return projectRepository.save(project);
    }

    public Project getProject(Long id) {
        return projectRepository.getProjectById(id);
    }

    public List<Project> getMyProjects(Long userId) {
        return projectRepository.getMyProjects(userId);
    }

    public Project updateSources(Long id, List<String> newSources) {
        List<Source> sources = new ArrayList<>();

        for (String url : newSources) {
            sources.add(new Source(
                    null,
                    url,
                    SourceStatus.ACTIVE,
                    OffsetDateTime.now()
            ));
        }
        return projectRepository.updateSources(id, sources);
    }

    public Project updateTags(Long id, List<String> newTags) {
        List<Tag> tags = new ArrayList<>();

        for (String tag : newTags) {
            tags.add(new Tag(
                    null,
                    tag
            ));
        }
        return projectRepository.updateTags(id, tags);
    }

    public void deleteProject(Long id) {
        projectRepository.deleteProject(id);
    }

    public void deleteSourceFromProject(Long projectId, Long sourceId) {
        projectRepository.deleteSourceFromProject(projectId, sourceId);
    }

    public void deleteTagFromProject(Long projectId, Long tagId) {
        projectRepository.deleteTagFromProject(projectId, tagId);
    }

    public void deleteSource(Long sourceId) {
        projectRepository.deleteSource(sourceId);
    }

    public void deleteTag(Long tagId) {
        projectRepository.deleteTag(tagId);
    }


}
