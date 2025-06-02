package com.quest.etna.model;

import jakarta.persistence.*;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "chapter")
public class Chapter {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private int id;

  @Column(name = "chapter_name", nullable = false, length = 255)
  private String chapterName;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "course_id", nullable = false)
  private Course course;

  @OneToMany(mappedBy = "chapter", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private List<Content> contents;

  @OneToMany(mappedBy = "chapter", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private List<Document> documents;

  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public String getChapterName() {
    return chapterName;
  }

  public void setChapterName(String chapterName) {
    this.chapterName = chapterName;
  }

  public Course getCourse() {
    return course;
  }

  public void setCourse(Course course) {
    this.course = course;
  }

  public List<Content> getContents() {
    return contents;
  }

  public void setContents(List<Content> contents) {
    this.contents = contents;
  }

  public List<Document> getDocuments() {
    return documents;
  }

  public void setDocuments(List<Document> documents) {
    this.documents = documents;
  }

  @Override
  public String toString() {
    return "Chapter{" +
        "id=" + id +
        ", chapterName='" + chapterName + '\'' +
        ", course=" + course +
        ", contents=" + contents +
        ", documents=" + documents +
        '}';
  }

  @Override
  public boolean equals(Object o) {
    if (this == o)
      return true;
    if (o == null || getClass() != o.getClass())
      return false;
    Chapter chapter = (Chapter) o;
    return id == chapter.id && Objects.equals(chapterName, chapter.chapterName)
        && Objects.equals(course, chapter.course) && Objects.equals(contents, chapter.contents)
        && Objects.equals(documents, chapter.documents);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, chapterName, course, contents, documents);
  }
}