package com.codereview.controller;

import com.codereview.dto.ReviewDTO;
import com.codereview.service.AiReviewService;
import com.codereview.service.GitHubService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/review")
@CrossOrigin(origins = "*")
public class ReviewController {

    private final GitHubService gitHubService;
    private final AiReviewService aiReviewService;

    public ReviewController(GitHubService gitHubService, AiReviewService aiReviewService) {
        this.gitHubService = gitHubService;
        this.aiReviewService = aiReviewService;
    }

    @PostMapping("/analyze")
    public ResponseEntity<?> analyzePr(@RequestBody ReviewDTO.ReviewRequest request) {
        try {
            GitHubService.PrIdentifier pr = gitHubService.parsePrUrl(request.getPrUrl());

            String title = gitHubService.fetchPrTitle(pr);
            List<ReviewDTO.FileChange> files = gitHubService.fetchChangedFiles(pr);

            String rawIssues = aiReviewService.analyzeDiff(title, files);
            String summary = aiReviewService.generateSummary(title, files);

            List<String> issues = Arrays.stream(rawIssues.split("\n"))
                .filter(line -> line.matches("^\\d+\\..*"))
                .map(line -> line.replaceFirst("^\\d+\\.\\s*", ""))
                .toList();

            ReviewDTO.ReviewResponse response = new ReviewDTO.ReviewResponse();
            response.setRepo(pr.owner + "/" + pr.repo);
            response.setPrNumber(pr.number);
            response.setPrTitle(title);
            response.setFilesChanged(files);
            response.setIssues(issues.isEmpty() ? List.of(rawIssues) : issues);
            response.setSummary(summary);

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(java.util.Map.of("error", "Failed to analyze PR: " + e.getMessage()));
        }
    }
}