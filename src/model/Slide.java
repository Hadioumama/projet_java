package model;

public class Slide {

    // Une slide = un seul contenu : texte, nom d'image ou lien
    private String content;

    public Slide(String content) {
        this.content = content;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    // Vrai si le contenu est une image (.jpg ou .png)
    public boolean isImage() {
        String c = content.toLowerCase();
        return c.endsWith(".jpg") || c.endsWith(".png");
    }

    // Vrai si le contenu est un lien internet
    public boolean isLink() {
        return content.startsWith("http");
    }
}