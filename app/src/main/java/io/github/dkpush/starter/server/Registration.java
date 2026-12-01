package io.github.dkpush.starter.server;

/** Immutable installation binding sent to an app-owned backend. Null memberId means anonymous. */
public record Registration(String appId, String installationId, String token, String memberId,
                           String serverId, long revision) {}
