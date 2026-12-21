package com.iqkv.foundation.iamservice.platformnote;

/**
 * Lifecycle status of a platform health note.
 *
 * <ul>
 *   <li>{@code OPEN}     – active issue or observation, visible to operators</li>
 *   <li>{@code RESOLVED} – issue has been addressed and closed</li>
 *   <li>{@code ARCHIVED} – retained for audit; hidden from the default list view</li>
 * </ul>
 */
public enum PlatformNoteStatus {
  OPEN,
  RESOLVED,
  ARCHIVED
}
