package com.iqkv.foundation.iamservice.platformnote.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.iqkv.foundation.iamservice.platformnote.PlatformNoteSeverity;
import com.iqkv.foundation.iamservice.platformnote.PlatformNoteStatus;

public final class PlatformNoteDtos {

  private PlatformNoteDtos() {
  }

  // ─── Requests ─────────────────────────────────────────────────────────────

  public record CreatePlatformNoteRequest(
      @NotBlank @Size(max = 200) String title,
      @NotBlank @Size(max = 5000) String body,
      @NotNull PlatformNoteSeverity severity) {
  }

  public record UpdatePlatformNoteRequest(
      @NotBlank @Size(max = 200) String title,
      @NotBlank @Size(max = 5000) String body,
      @NotNull PlatformNoteSeverity severity,
      @NotNull PlatformNoteStatus status) {
  }

  public record PatchPlatformNoteRequest(
      @Size(max = 200) String title,
      @Size(max = 5000) String body,
      PlatformNoteSeverity severity,
      PlatformNoteStatus status) {
  }

  // ─── Query ────────────────────────────────────────────────────────────────

  public record PlatformNoteListQuery(
      Integer page,
      Integer size,
      String search,
      PlatformNoteSeverity severity,
      PlatformNoteStatus status,
      String sortBy,
      String sortDir) {
  }

  // ─── Responses ────────────────────────────────────────────────────────────

  public record PlatformNoteResponse(
      UUID id,
      String title,
      String body,
      PlatformNoteSeverity severity,
      PlatformNoteStatus status,
      UUID createdBy,
      LocalDateTime createdAt,
      LocalDateTime updatedAt) {
  }

  public record PagedPlatformNoteResponse(
      List<PlatformNoteResponse> content,
      int page,
      int size,
      long totalElements,
      int totalPages) {
  }

  public record PlatformNoteCountResponse(long total) {
  }
}
