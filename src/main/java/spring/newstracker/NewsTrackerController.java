package spring.newstracker;

import jakarta.annotation.Nonnull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/newstracker")
public class NewsTrackerController {
    private final NewsTrackerService newsTrackerService;
    private final CreateProjectRequestValidator validator;

    private static final Logger log = LoggerFactory.getLogger(NewsTrackerController.class);

    public NewsTrackerController(
            @Nonnull NewsTrackerService newsTrackerService,
            @Nonnull CreateProjectRequestValidator validator
    ) {
        this.newsTrackerService = newsTrackerService;
        this.validator = validator;
    }

    @PostMapping("/create/project")
    public ResponseEntity<CreateProjectResponseDTO> createProject(
            @Nonnull @RequestBody CreateProjectRequestDTO requestDTO
    ) {
        log.info("Called createProject");
        validator.validate(requestDTO);
        Long userId = 10L;
        return ResponseEntity.status(201)
                .body(toNewsTrackerCreateProjectResponse(newsTrackerService.createProject(
                        userId, requestDTO.name(), requestDTO.src(), requestDTO.tags()
                )));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GetProjectResponseDTO> getProject(
            @Nonnull @PathVariable("id") Long id
    ) {
        log.info("Called getProject: id={}", id);

        Project project = newsTrackerService.getProject(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(toNewsTrackerGetProjectResponse(project));
    }

    @GetMapping("{userId}")
    public ResponseEntity<List<GetProjectResponseDTO>> getMyProjects(
            @Nonnull @PathVariable("userId") Long userId
    ) {
        log.info("Called getMyProjects: userId={}", userId);

        List<Project> projects = newsTrackerService.getMyProjects(userId);
        return ResponseEntity.status(HttpStatus.OK)
                .body(projects.stream().map(this::toNewsTrackerGetProjectResponse).toList());
    }

    @PostMapping("/{id}/sources")
    public ResponseEntity<GetProjectResponseDTO> updateSources(
            @Nonnull @PathVariable("id") Long id, @RequestBody List<String> newSources
    ) {
        log.info("Called updateSources: id={}", id);

        Project project = newsTrackerService.updateSources(id, newSources);
        return ResponseEntity.status(HttpStatus.OK)
                .body(toNewsTrackerGetProjectResponse(project));
    }

    @PostMapping("/{id}/tags")
    public ResponseEntity<GetProjectResponseDTO> updateTags(
            @Nonnull @PathVariable("id") Long id, @RequestBody List<String> newTags
    ) {
        log.info("Called updateTags: id={}", id);

        Project project = newsTrackerService.updateTags(id, newTags);
        return ResponseEntity.status(HttpStatus.OK)
                .body(toNewsTrackerGetProjectResponse(project));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(
            @Nonnull @PathVariable("id") Long id
    ) {
        log.info("Called deleteProject: id={}", id);
        newsTrackerService.deleteProject(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{projectId}/sources/{sourceId}")
    public ResponseEntity<Void> deleteSourceFromProject(
            @Nonnull @PathVariable("projectId") Long projectId,
            @Nonnull @PathVariable("sourceId") Long sourceId
    ) {
        log.info("Called deleteSourceFromProject, project: id={}", projectId);
        log.info("Called deleteSourceFromProject, source: id={}", sourceId);
        newsTrackerService.deleteSourceFromProject(projectId, sourceId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{projectId}/tags/{tagId}")
    public ResponseEntity<Void> deleteTagFromProject(
            @Nonnull @PathVariable("projectId") Long projectId,
            @Nonnull @PathVariable("tagId") Long tagId
    ) {
        log.info("Called deleteTagFromProject, project: id={}", projectId);
        log.info("Called deleteTagFromProject, tag: id={}", tagId);
        newsTrackerService.deleteTagFromProject(projectId, tagId);
        return ResponseEntity.ok().build();
    }

    private CreateProjectResponseDTO toNewsTrackerCreateProjectResponse(Project project) {
        return new CreateProjectResponseDTO(project.name(), project.src(), project.tags());
    }

    private GetProjectResponseDTO toNewsTrackerGetProjectResponse(Project project) {
        return new GetProjectResponseDTO(project.name(), project.src(), project.tags());
    }
}
