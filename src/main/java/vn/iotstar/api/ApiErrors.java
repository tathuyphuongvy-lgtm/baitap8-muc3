package vn.iotstar.api;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingRequestValueException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import vn.iotstar.catalog.CatalogException;

@RestControllerAdvice
public class ApiErrors {
    @ExceptionHandler(CatalogException.class)
    ResponseEntity<Response<Void>> handle(CatalogException exception) {
        return error(exception.status(), exception.getMessage());
    }

    @ExceptionHandler({MissingRequestValueException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<Response<Void>> invalidRequest() {
        return error(HttpStatus.BAD_REQUEST, "Tham số bị thiếu hoặc sai định dạng.");
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ResponseEntity<Response<Void>> largeIcon() {
        return error(HttpStatus.PAYLOAD_TOO_LARGE, "Biểu tượng phải có dung lượng tối đa 2 MB.");
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    ResponseEntity<Response<Void>> conflictingUpdate() {
        return error(HttpStatus.CONFLICT, "Danh mục vừa thay đổi. Hãy tải lại dữ liệu.");
    }

    private ResponseEntity<Response<Void>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Response.error(message));
    }
}
