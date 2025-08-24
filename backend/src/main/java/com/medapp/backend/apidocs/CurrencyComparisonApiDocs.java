package com.medapp.backend.apidocs;

import com.medapp.backend.dto.ApiResponse;
import com.medapp.backend.dto.CurrencyComparisonRequest;
import com.medapp.backend.dto.ProviderComparisonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.List;

@Tag(name = "Currency Comparison", description = "APIs for comparing currency exchange rates across different providers")
public interface CurrencyComparisonApiDocs {

    @Operation(summary = "Get currency comparison from all providers", description = "Retrieves currency comparison data from all available providers for the specified amount and currencies")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successfully retrieved comparison data", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class), examples = @ExampleObject(value = """
                    {
                        "status": "SUCCESS",
                        "message": "Data retrieved successfully",
                        "data": [
                            {
                                "provider": "Wise",
                                "rate": "83.45",
                                "fee": "$5.00",
                                "recipientGets": "₹83,450.00",
                                "logoUrl": "https://wise.com/logo.png"
                            }
                        ],
                        "timestamp": "2024-01-01T12:00:00"
                    }
                    """))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request parameters", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class)))
    })
    ResponseEntity<ApiResponse<List<ProviderComparisonResult>>> getAllComparisons(
            @Parameter(description = "Currency comparison request", required = true) @Valid @RequestBody CurrencyComparisonRequest request);

}
