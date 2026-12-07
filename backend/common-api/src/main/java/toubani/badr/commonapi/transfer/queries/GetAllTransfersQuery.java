package toubani.badr.commonapi.transfer.queries;

/**
 * @param status optional status filter (PENDING, EXECUTED...), empty string returns everything
 */
public record GetAllTransfersQuery(String status) {
}
