package com.rabb.clientsmanagenment.application.port.out;

import com.rabb.clientsmanagenment.domain.model.EmailDestinationModel;

public interface EmailSenderPort {
  void send(EmailDestinationModel destination);
}
