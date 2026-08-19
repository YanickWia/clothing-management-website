package com.mcgill.ecse321.backend.dto.response;

public class EmployeeDto extends AccountDto {
  public EmployeeDto(){
    super();
  }

  public EmployeeDto(int id, String email, String name){
    super(id, email, name);
  }

}
