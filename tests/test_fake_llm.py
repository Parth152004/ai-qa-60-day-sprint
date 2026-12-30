import asyncio
import logging
import time
import re
import pytest

from aiqa.fake_llm import classify, classify_many, classify_with_timeout


async def test_single_call_returns_label(ticket):
    result = await classify_with_timeout(ticket, timeout=1, delay=0.01)
    assert result.label == "bug"

async def test_fast_call_within_timeout(ticket):
    result = await classify_with_timeout(ticket, timeout=1, delay=0.01)
    assert result.label == "bug"

async def test_batch_of_10(ticket_factory):
    tickets = [ticket_factory(id=i) for i in range(10)]
    start = time.perf_counter()
    results = await classify_many(tickets)
    seconds = time.perf_counter() - start

    assert [r.label for r in results] == ["bug"] * 10
    assert seconds < 1  # one call's delay, not ten

async def test_slow_call_times_out(valid_ticket):
    with pytest.raises(asyncio.TimeoutError):
        await classify_with_timeout(valid_ticket, timeout=0.05, delay=0.2)


async def test_latency_is_logged(valid_ticket, caplog):
    caplog.set_level(logging.INFO)
    await classify(valid_ticket)
    assert re.search(r"\d+(\.\d+)?\s*ms", caplog.text)