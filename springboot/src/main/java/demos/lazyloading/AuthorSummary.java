package demos.lazyloading;

//Author @dsa.java.hub

/** A plain data object (DTO): safe to use anywhere because it holds no lazy collections. */
public record AuthorSummary(String name, int bookCount) {
}
