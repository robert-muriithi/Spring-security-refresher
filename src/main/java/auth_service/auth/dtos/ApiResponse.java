package auth_service.auth.dtos;

public class ApiResponse<T> {
    private T data;
    private String statusMessage;
    private int statusCode;

    public ApiResponse() {}

    public ApiResponse(T data, String statusMessage, int statusCode) {
        this.data = data;
        this.statusMessage = statusMessage;
        this.statusCode = statusCode;
    }

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(data, "Success", 200);
    }

    public static <T> ApiResponse<T> error(String message, int status) {
        return new ApiResponse<>(null, message, status);
    }

    public T getData() { return data; }
    public void setData(T data) { this.data = data; }

    public String getStatusMessage() { return statusMessage; }
    public void setStatusMessage(String statusMessage) { this.statusMessage = statusMessage; }

    public int getStatusCode() { return statusCode; }
    public void setStatusCode(int statusCode) { this.statusCode = statusCode; }
}
