import asyncio
import logging

import pytest

from aiqa.fake_llm import classify, classify_many, classify_with_timeout


async def test_single_call_returns_label(valid_ticket):
    result = await classify(valid_ticket)
    assert result.label == "bug"

async def test_batch_of_10(ticket_factory):
    tickets = [ticket_factory(id=i) for i in range(10)]
    results = await classify_many(tickets)
    assert len(results) == 10


async def test_slow_call_times_out(valid_ticket):
    with pytest.raises(asyncio.TimeoutError):
        await classify_with_timeout(valid_ticket, timeout=0.05, delay=0.2)


async def test_latency_is_logged(valid_ticket, caplog):
    caplog.set_level(logging.INFO)
    await classify(valid_ticket)
    assert "ms" in caplog.text