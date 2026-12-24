package br.com.horizonte.contact.dto;

import jakarta.validation.constraints.NotNull;

public record ReadUpdate(@NotNull(message = "Specify whether the message has been read.") Boolean read) {
}
