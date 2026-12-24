package br.com.horizonte.contact.dto;

import java.util.List;

public record ContactPage(List<AdminContact> contacts, boolean hasMore, long unread) {
}
