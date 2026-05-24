from fastapi import FastAPI, Query
from fastapi.middleware.cors import CORSMiddleware
from prophet.serialize import model_from_json
import pandas as pd

app = FastAPI()

with open('models/serialized_model.json', 'r') as fin:
    model = model_from_json(fin.read())  # Load model

origins = [
    "http://spring-boot-app:8080",
]

app.add_middleware(
    CORSMiddleware,
    allow_origins=origins,
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

@app.get("/api/v1/health")
async def health():
    return {"status": "200",
            "message": "Server running"}


@app.get("/api/v1/forecast")
async def forecast(range: str = Query("range")):

    # Predict dư để đảm bảo đủ data
    future = model.make_future_dataframe(periods=400, freq="D")
    future["voucher"] = 0

    forecast = model.predict(future)

    today = pd.Timestamp.now().normalize()

    # WEEKLY lấy 7 ngày
    if range == "WEEKLY":
        start = today - pd.Timedelta(days=today.weekday())
        end = start + pd.Timedelta(days=6)

        df = forecast[
            (forecast["ds"] >= start) &
            (forecast["ds"] <= end)
        ][["ds", "yhat"]]

        return [
            {
                "dateLabel": row["ds"].strftime("%Y-%m-%d"),
                "revenue": float(row["yhat"]),
            }
            for _, row in df.iterrows()
        ]


    # MONTHLY group theo tuần
    elif range == "MONTHLY":
        start = today.replace(day=1)
        end = (start + pd.offsets.MonthEnd(0))

        df = forecast[
            (forecast["ds"] >= start) &
            (forecast["ds"] <= end)
        ][["ds", "yhat"]].copy()

        # group theo tuần
        df["week"] = ((df["ds"].dt.day - 1) // 7) + 1

        grouped = df.groupby("week")["yhat"].mean().reset_index()

        return [
            {
                "dateLabel": f"Week {int(row['week'])}",
                "revenue": float(row["yhat"]),
            }
            for _, row in grouped.iterrows()
        ]

    # YEARLY group theo tháng
    elif range == "YEARLY":
        start = today.replace(month=1, day=1)
        end = today.replace(month=12, day=31)

        df = forecast[
            (forecast["ds"] >= start) &
            (forecast["ds"] <= end)
        ][["ds", "yhat"]]

        # group theo tháng
        df["month"] = df["ds"].dt.month

        grouped = df.groupby("month")["yhat"].mean().reset_index()

        return [
            {
                "dateLabel": f"Month {int(row['month'])}",
                "revenue": float(row["yhat"]),
            }
            for _, row in grouped.iterrows()
        ]

    # Default
    else:
        return []