package petstore.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

/** A pet as the API sends and receives it. Fields that are null are left out of the JSON. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Pet(Long id, Category category, String name, List<String> photoUrls, List<Tag> tags, String status) {

    public record Category(long id, String name) {}

    public record Tag(long id, String name) {}

    public Pet withId(long newId) {
        return new Pet(newId, category, name, photoUrls, tags, status);
    }

    public Pet withName(String newName) {
        return new Pet(id, category, newName, photoUrls, tags, status);
    }

    public Pet withStatus(String newStatus) {
        return new Pet(id, category, name, photoUrls, tags, newStatus);
    }
}
