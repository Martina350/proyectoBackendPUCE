package com.puce.resourceloop.usuarios.dto;

import java.time.Instant;

/** Token emitido al iniciar sesión. */
public record LoginResponse(String token, Instant expiraEn) {
}
