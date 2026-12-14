package com.app.Ecom_application.Exception;

public class UserNotFoundException extends  RuntimeException
{
    public UserNotFoundException(String message)
    {
     super(message);
    }

}
