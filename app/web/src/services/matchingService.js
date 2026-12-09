import api from './api.js'

export async function getMatchesByProponent(proponentId) {
  const { data } = await api.get(`/api/v1/proponents/${proponentId}/matches`)
  return data
}

export async function getMatchDetail(proponentId, fundingCallId) {
  const { data } = await api.get(
    `/api/v1/proponents/${proponentId}/matches/${fundingCallId}`,
  )
  return data
}

const matchingService = { getMatchesByProponent, getMatchDetail }

export default matchingService
