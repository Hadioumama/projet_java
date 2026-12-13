package model;

public class Slide {

    // Une slide = un seul contenu : texte, chemin d'une image ou lien
    private String content;

    public Slide(String content) {
        setContent(content);
    }

    public String getContent() {
        return content;
    }

    // Jamais null : un contenu absent devient un texte vide
    public void setContent(String content) {
        this.content = (content == null) ? "" : content.trim();
    }

    // Vrai si le contenu est une image (.jpg, .jpeg, .png ou .gif)
    public boolean isImage() {
        String c = content.toLowerCase();
        return c.endsWith(".jpg") || c.endsWith(".jpeg")
                || c.endsWith(".png") || c.endsWith(".gif");
    }

    // Vrai si le contenu est un lien internet
    public boolean isLink() {
        String c = content.toLowerCase();
        return c.startsWith("http://") || c.startsWith("https://");
    }
}