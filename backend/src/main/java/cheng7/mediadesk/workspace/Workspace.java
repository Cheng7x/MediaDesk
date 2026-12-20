package cheng7.mediadesk.workspace;

public class Workspace {
    private Long id;
    private String name;

    public Workspace() {}

    public Workspace(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
