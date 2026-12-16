import { useCallback, useEffect, useMemo, useState } from "react";
import api, { resetLedgerPage, useGetTransactionsQuery, type GetTransactionsArgs } from "@/store/api/apiSlice";
import { ledgerRefreshFinished } from "@/store/slices/plaidSlice";
import { useAppDispatch, useAppSelector } from "@/hooks/useRedux";
import { PAGINATION_LIMIT } from "@/constants/appConfig";

const NO_TRANSACTIONS: never[] = [];

type UseTransactionSearchParams = Pick<
  GetTransactionsArgs, "currentMonth" | "currentYear" | "budgetId" | "category" | "ledgerKind" | "minAmount" | "maxAmount"
>;

/** Subscribes to one ledger scope and uses its authoritative pagination metadata. */
export function useTransactionSearch({
  currentMonth,
  currentYear,
  budgetId,
  category,
  ledgerKind,
  minAmount,
  maxAmount,
}: UseTransactionSearchParams) {
  const dispatch = useAppDispatch();
  const failedImport = useAppSelector((state) =>
    state.plaid?.ledgerRefresh?.status === "failed" ? state.plaid.ledgerRefresh.requestId : null,
  );
  const [searchQuery, setSearchQuery] = useState("");
  const normalizedQuery = searchQuery.trim();
  const [debouncedQuery, setDebouncedQuery] = useState("");

  useEffect(() => {
    if (!normalizedQuery) {
      setDebouncedQuery("");
      return;
    }
    const timer = setTimeout(() => setDebouncedQuery(normalizedQuery), 350);
    return () => clearTimeout(timer);
  }, [normalizedQuery]);

  const searchPending = normalizedQuery !== debouncedQuery;
  const args = useMemo<GetTransactionsArgs>(() => ({
    currentMonth,
    currentYear,
    searchQuery: debouncedQuery,
    budgetId,
    category,
    ledgerKind,
    minAmount,
    maxAmount,
    page: 1,
    limit: PAGINATION_LIMIT,
  }), [currentMonth, currentYear, debouncedQuery, budgetId, category, ledgerKind, minAmount, maxAmount]);

  const query = useGetTransactionsQuery(args, { skip: searchPending });
  const pagination = query.currentData?.pagination;

  const refreshTransactions = useCallback(async () => {
    const result = await dispatch(resetLedgerPage({ ...args, searchQuery: normalizedQuery }));
    if (failedImport && result?.isSuccess) {
      dispatch(ledgerRefreshFinished({ requestId: failedImport, successful: true }));
    }
    return result;
  }, [args, dispatch, failedImport, normalizedQuery]);

  const error = !searchPending && query.error && typeof query.error === "object" && "error" in query.error
    ? String(query.error.error)
    : null;
  // Cache invalidation can refetch the last loaded page without appending.
  const loadMoreError = Boolean(
    error && pagination?.hasNextPage && query.originalArgs?.page === pagination.currentPage + 1,
  );

  const handleLoadMore = useCallback(() => {
    if (searchPending || query.isFetching || !pagination?.hasNextPage) return;
    // A failed append keeps the previous rows cached under the same scope.
    void dispatch(api.endpoints.getTransactions.initiate(
      { ...args, page: pagination.currentPage + 1 },
      { subscribe: false, forceRefetch: loadMoreError },
    ));
  }, [args, dispatch, loadMoreError, pagination, query.isFetching, searchPending]);

  return {
    searchQuery,
    setSearchQuery,
    transactions: searchPending ? NO_TRANSACTIONS : query.currentData?.transaction ?? NO_TRANSACTIONS,
    refreshTransactions,
    handleLoadMore,
    isLoading: searchPending || query.isFetching,
    isLoadingMore: query.isFetching && Boolean(pagination),
    hasCurrentData: !searchPending && query.currentData !== undefined,
    hasNextPage: !searchPending && (pagination?.hasNextPage ?? false),
    error,
    loadMoreError,
  };
}
