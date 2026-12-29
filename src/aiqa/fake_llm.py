from asyncio import timeout
from aiqa.models import Ticket, LLMClassification
import time
import logging
import asyncio

logger = logging.getLogger(__name__)

async def classify(ticket:Ticket, delay: float = 0.2) -> LLMClassification:
    start = time.perf_counter()
    await asyncio.sleep(delay)
    result = LLMClassification(
        label=ticket.category.value,
        confidence=0.9,
        reasoning=f"based on the title: {ticket.title}",
    )
    ms = (time.perf_counter()-start) * 1000
    logger.info('Ticket %s classified in %0.0f ms', ticket.id,ms)
    return result

async def classify_with_timeout(ticket: Ticket, timeout: float = 1.0, delay:float=0.2):
    return await asyncio.wait_for(classify(ticket,delay),timeout)

async def classify_many(tickets: list[Ticket], timeout: float=1.0):
    return await asyncio.gather(*(classify_with_timeout(t,timeout) for t in tickets))