package ifmo.poster.file.domain;

public record FileContent(StoredFile metadata, byte[] bytes) {
    public FileContent {
        bytes = bytes.clone();
    }

    @Override
    public byte[] bytes() {
        return bytes.clone();
    }
}
