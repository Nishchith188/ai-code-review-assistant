package com.codereview.service;

import com.codereview.dto.ReviewDTO;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class GitHubService {

    @org.springframework.beans.factory.annotation.Value("${github.token:}")
    private String githubToken;

    private static final Pattern PR_URL_PATTERN =
        Pattern.compile("github\\.com/([^/]+)/([^/]+)/pull/(\\d+)");

    private final RestTemplate restTemplate = new RestTemplate();

    private HttpHeaders buildHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Accept", "application/vnd.github+json");
        if (githubToken != null && !githubToken.isBlank()) {
            headers.set("Authorization", "Bearer " + githubToken);
        }
        return headers;
    }
    public static class PrIdentifier {
        public final String owner;
        public final String repo;
        public final int number;
        public PrIdentifier(String owner, String repo, int number) {
            this.owner = owner; this.repo = repo; this.number = number;
        }
    }

    public PrIdentifier parsePrUrl(String url) {
        Matcher m = PR_URL_PATTERN.matcher(url);
        if (!m.find()) {
            throw new IllegalArgumentException(
                "Invalid GitHub PR URL. Expected format: https://github.com/owner/repo/pull/123");
        }
        return new PrIdentifier(m.group(1), m.group(2), Integer.parseInt(m.group(3)));
    }

    public String fetchPrTitle(PrIdentifier pr) {
        String url = String.format("https://api.github.com/repos/%s/%s/pulls/%d",
            pr.owner, pr.repo, pr.number);
        HttpEntity<Void> entity = new HttpEntity<>(buildHeaders());

        ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);
        if (response.getBody() != null) {
            Object title = response.getBody().get("title");
            return title != null ? title.toString() : "Untitled PR";
        }
        return "Untitled PR";
    }

    @SuppressWarnings("unchecked")
    public List<ReviewDTO.FileChange> fetchChangedFiles(PrIdentifier pr) {
        String url = String.format("https://api.github.com/repos/%s/%s/pulls/%d/files",
            pr.owner, pr.repo, pr.number);
        HttpEntity<Void> entity = new HttpEntity<>(buildHeaders());

        ResponseEntity<List> response = restTemplate.exchange(url, HttpMethod.GET, entity, List.class);
        List<ReviewDTO.FileChange> files = new ArrayList<>();

        if (response.getBody() != null) {
            for (Object item : response.getBody()) {
                Map<String, Object> fileMap = (Map<String, Object>) item;
                ReviewDTO.FileChange fc = new ReviewDTO.FileChange();
                fc.setFileName((String) fileMap.get("filename"));
                fc.setAdditions((Integer) fileMap.getOrDefault("additions", 0));
                fc.setDeletions((Integer) fileMap.getOrDefault("deletions", 0));
                fc.setPatch((String) fileMap.getOrDefault("patch", ""));
                files.add(fc);
            }
        }
        return files;
    }
}