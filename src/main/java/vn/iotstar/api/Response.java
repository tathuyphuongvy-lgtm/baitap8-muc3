package vn.iotstar.api;

public record Response<T>(boolean status, String message, T body) {
    static <T> Response<T> ok(String message, T body) {
        return new Response<>(true, message, body);
    }

    static Response<Void> error(String message) {
        return new Response<>(false, message, null);
    }
}
