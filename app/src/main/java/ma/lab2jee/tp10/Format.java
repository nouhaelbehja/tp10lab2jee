package ma.lab2jee.tp10;

enum Format {
    JSON("application/json"),
    XML("application/xml");

    final String mediaType;

    Format(String mediaType) {
        this.mediaType = mediaType;
    }
}
