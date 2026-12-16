package cheng7.mediadesk.auth;

public record CsrfResponse(
    String headerName,
    String token
)
{}

