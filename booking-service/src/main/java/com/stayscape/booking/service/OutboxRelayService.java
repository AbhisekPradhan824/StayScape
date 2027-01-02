package com.stayscape.booking.service;

public interface OutboxRelayService {
	int publishPendingEvents();

}
