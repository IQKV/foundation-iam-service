package com.iqkv.foundation.iamservice.platformnote;

import java.util.UUID;

import com.iqkv.foundation.iamservice.platformnote.dto.PlatformNoteDtos;

public interface PlatformNoteService {

  PlatformNoteDtos.PlatformNoteResponse create(UUID actorId, PlatformNoteDtos.CreatePlatformNoteRequest request);

  PlatformNoteDtos.PlatformNoteResponse update(UUID id, PlatformNoteDtos.UpdatePlatformNoteRequest request);

  PlatformNoteDtos.PlatformNoteResponse patch(UUID id, PlatformNoteDtos.PatchPlatformNoteRequest request);

  void delete(UUID id);

  PlatformNoteDtos.PlatformNoteResponse getById(UUID id);

  PlatformNoteDtos.PagedPlatformNoteResponse list(PlatformNoteDtos.PlatformNoteListQuery query);

  PlatformNoteDtos.PlatformNoteCountResponse count(PlatformNoteDtos.PlatformNoteListQuery query);
}
