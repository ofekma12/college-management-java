package college.model;

import java.util.LinkedHashSet;
import java.util.Set;

public class Doctor extends Lecturer implements Researcher {
    private static final long serialVersionUID = 1L;

    private final Set<String> articles = new LinkedHashSet<>();

    public Doctor(String name, int id, String degreeName, int salary) {
        this(name, id, DegreeType.DOCTOR, degreeName, salary);
    }

    protected Doctor(String name, int id, DegreeType degreeType, String degreeName, int salary) {
        super(name, id, degreeType, degreeName, salary);
    }

    @Override
    public boolean addArticle(String article) {
        return articles.add(article);
    }

    @Override
    public void removeArticle(String article) {
        articles.remove(article);
    }

    @Override
    public int getArticleCount() {
        return articles.size();
    }

    @Override
    public String toString() {
        return super.toString() + " articles=" + articles.size();
    }
}
