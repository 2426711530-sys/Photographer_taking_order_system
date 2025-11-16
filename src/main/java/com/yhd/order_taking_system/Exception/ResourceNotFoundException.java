   package com.yhd.order_taking_system.Exception;

   public class ResourceNotFoundException extends RuntimeException {
       public ResourceNotFoundException() {
           super();
       }

       public ResourceNotFoundException(String message) {
           super(message);
       }

       public ResourceNotFoundException(String message, Throwable cause) {
           super(message, cause);
       }
   }
   