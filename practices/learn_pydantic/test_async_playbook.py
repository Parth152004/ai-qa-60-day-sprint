import asyncio
import time

import pytest


async def fack_call(n:int) -> str:
    await asyncio.sleep(2)
    print(f'{n} come and work is done')
    return f'{n} is return'

async def main():
    start_time = time.perf_counter()
    results = await asyncio.gather(*(fack_call(i) for i in range(10)))
    print(results, f"{time.perf_counter() - start_time:.1f}s")

asyncio.run(main())

@pytest.mark.asyncio
async def test_timeout_reais():
    with pytest.raises(TimeoutError):
        await asyncio.wait_for(fack_call(1),timeout=0.1)

asyncio.run(test_timeout_reais())