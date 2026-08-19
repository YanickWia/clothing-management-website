package com.mcgill.ecse321.backend.dto.response;

public class ManagerDto extends EmployeeDto {
  public ManagerDto(){
    super();
  }

  public ManagerDto(int id, String email, String name){
    super(id, email, name);
  }

}