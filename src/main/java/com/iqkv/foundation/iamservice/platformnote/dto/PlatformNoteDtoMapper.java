package com.iqkv.foundation.iamservice.platformnote.dto;

import com.iqkv.foundation.iamservice.platformnote.PlatformNote;
import com.iqkv.foundation.iamservice.platformnote.PlatformNoteStatus;

public final class PlatformNoteDtoMapper {

  private PlatformNoteDtoMapper() {
  }

  public static PlatformNote toEntity(final PlatformNoteDtos.CreatePlatformNoteRequest request) {
    final PlatformNote note = new PlatformNote();
    note.setTitle(request.title());
    note.setBody(request.body());
    note.setSeverity(request.severity());
    note.setStatus(PlatformNoteStatus.OPEN);
    return note;
  }

  public static PlatformNoteDtos.PlatformNoteResponse toResponse(final PlatformNote note) {
    return new PlatformNoteDtos.PlatformNoteResponse(
        note.getId(),
        note.getTitle(),
        note.getBody(),
        note.getSeverity(),
        note.getStatus(),
        note.getCreatedBy(),
        note.getCreatedAt(),
        note.getUpdatedAt()
    );
  }
}
