package com.codereview.dto;

import java.util.List;

public class ReviewDTO {

    public static class ReviewRequest {
        private String prUrl;
        public String getPrUrl() { return prUrl; }
        public void setPrUrl(String v) { this.prUrl = v; }
    }

    public static class FileChange {
        private String fileName;
        private int additions;
        private int deletions;
        private String patch;

        public String getFileName() { return fileName; }
        public void setFileName(String v) { this.fileName = v; }
        public int getAdditions() { return additions; }
        public void setAdditions(int v) { this.additions = v; }
        public int getDeletions() { return deletions; }
        public void setDeletions(int v) { this.deletions = v; }
        public String getPatch() { return patch; }
        public void setPatch(String v) { this.patch = v; }
    }

    public static class ReviewResponse {
        private String repo;
        private int prNumber;
        private String prTitle;
        private List<FileChange> filesChanged;
        private List<String> issues;
        private String summary;

        public String getRepo() { return repo; }
        public void setRepo(String v) { this.repo = v; }
        public int getPrNumber() { return prNumber; }
        public void setPrNumber(int v) { this.prNumber = v; }
        public String getPrTitle() { return prTitle; }
        public void setPrTitle(String v) { this.prTitle = v; }
        public List<FileChange> getFilesChanged() { return filesChanged; }
        public void setFilesChanged(List<FileChange> v) { this.filesChanged = v; }
        public List<String> getIssues() { return issues; }
        public void setIssues(List<String> v) { this.issues = v; }
        public String getSummary() { return summary; }
        public void setSummary(String v) { this.summary = v; }
    }
}