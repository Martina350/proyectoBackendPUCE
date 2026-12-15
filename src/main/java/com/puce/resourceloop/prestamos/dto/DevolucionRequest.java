package com.puce.resourceloop.prestamos.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/** Items que se devuelven en esta operación. */
public record DevolucionRequest(@NotEmpty List<@Valid ItemDevolucionRequest> items) {
}