
package model;

public class Slide {

    private String content;

    public Slide(String content) {
        this.content = (content == null) ? "" : content;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = (content == null) ? "" : content;
    }

    public boolean isImage() {
        String c = content.toLowerCase();

        return c.endsWith(".jpg")
                || c.endsWith(".jpeg")
                || c.endsWith(".png");
    }

    public boolean isLink() {
        return content.startsWith("http://")
                || content.startsWith("https://");
    }
}
