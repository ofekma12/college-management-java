package college.model;

/** Only lecturers who publish implement this, so the others do not carry unused methods. */
public interface Researcher {
    String getName();

    /** Returns false if the article was already there. */
    boolean addArticle(String article);

    void removeArticle(String article);

    int getArticleCount();
}
