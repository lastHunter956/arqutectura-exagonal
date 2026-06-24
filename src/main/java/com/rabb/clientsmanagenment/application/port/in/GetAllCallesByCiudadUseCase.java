package com.rabb.clientsmanagenment.application.port.in;

import java.util.List;

public interface GetAllCallesByCiudadUseCase {
    List<String> execute(String ciudad);
}
