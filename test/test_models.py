import pytest
from pydantic import ValidationError


@pytest.mark.parametrize(
    "field, bad_value",
    [("priority","urgent"),("category","spam"),("title","  ")],
    ids=["priority_not_allowed","category_not_allowed","title_only_spaces"],
)
def test_bad_ticket_rejected(ticket_factory, field, bad_value):
    with pytest.raises(ValidationError) as exc:
        ticket_factory(**{field:bad_value})
    assert exc.value.errors()[0]["loc"] == (field,)
