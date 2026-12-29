package college.command;

import college.model.Researcher;

public class AddArticleCommand implements Command {
    private final Researcher researcher;
    private final String article;

    public AddArticleCommand(Researcher researcher, String article) {
        this.researcher = researcher;
        this.article = article;
    }

    @Override
    public boolean execute() {
        return researcher.addArticle(article);
    }

    @Override
    public void undo() {
        researcher.removeArticle(article);
    }

    @Override
    public String getDescription() {
        return "Add article \"" + article + "\" to \"" + researcher.getName() + "\"";
    }
}
