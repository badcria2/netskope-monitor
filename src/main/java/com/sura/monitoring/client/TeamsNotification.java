package com.sura.monitoring.client;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class TeamsNotification {

    @JsonProperty("@type")
    private String type = "MessageCard";

    @JsonProperty("@context")
    private String context = "https://schema.org/extensions";

    @JsonProperty("summary")
    private String summary;

    @JsonProperty("themeColor")
    private String themeColor;

    @JsonProperty("title")
    private String title;

    @JsonProperty("text")
    private String text;

    @JsonProperty("sections")
    private List<Section> sections;

    public TeamsNotification() {}

    public TeamsNotification(String title, String text, String themeColor) {
        this.title = title;
        this.text = text;
        this.themeColor = themeColor;
        this.summary = title;
    }

    public static class Section {
        @JsonProperty("activityTitle")
        private String activityTitle;

        @JsonProperty("activitySubtitle")
        private String activitySubtitle;

        @JsonProperty("facts")
        private List<Fact> facts;

        public Section() {}

        public Section(String activityTitle, String activitySubtitle, List<Fact> facts) {
            this.activityTitle = activityTitle;
            this.activitySubtitle = activitySubtitle;
            this.facts = facts;
        }

        // Getters and Setters
        public String getActivityTitle() { return activityTitle; }
        public void setActivityTitle(String activityTitle) { this.activityTitle = activityTitle; }

        public String getActivitySubtitle() { return activitySubtitle; }
        public void setActivitySubtitle(String activitySubtitle) { this.activitySubtitle = activitySubtitle; }

        public List<Fact> getFacts() { return facts; }
        public void setFacts(List<Fact> facts) { this.facts = facts; }
    }

    public static class Fact {
        @JsonProperty("name")
        private String name;

        @JsonProperty("value")
        private String value;

        public Fact() {}

        public Fact(String name, String value) {
            this.name = name;
            this.value = value;
        }

        // Getters and Setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getValue() { return value; }
        public void setValue(String value) { this.value = value; }
    }

    // Getters and Setters
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getContext() { return context; }
    public void setContext(String context) { this.context = context; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public String getThemeColor() { return themeColor; }
    public void setThemeColor(String themeColor) { this.themeColor = themeColor; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public List<Section> getSections() { return sections; }
    public void setSections(List<Section> sections) { this.sections = sections; }
}