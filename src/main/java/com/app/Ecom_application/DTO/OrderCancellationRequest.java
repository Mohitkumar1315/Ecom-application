package com.app.Ecom_application.DTO;   
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
@Data
public class OrderCancellationRequest 
{
    @NotBlank(message = "Cancellation reason is required")
    @Size(max=500 ,message="Reason can not be exceed 500 characters")
    private String cancellationReason;
}
