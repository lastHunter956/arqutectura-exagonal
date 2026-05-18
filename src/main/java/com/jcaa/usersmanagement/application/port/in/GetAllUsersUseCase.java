package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.domain.model.UserModel;
import com.rabb.clientsmanagenment.application.port.in.GetAllClienteUseCase;

import java.util.List;

public interface GetAllUsersUseCase {
  List<UserModel> execute();
}
